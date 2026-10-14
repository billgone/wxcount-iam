  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, field_validator
from typing import Any, ClassVar, Dict, List, Optional
from typing_extensions import Annotated
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class ResolveRequest(BaseModel):
     # noqa: E501
    permission: Annotated[str, Field(min_length=1, strict=True)]
    resource_id: Annotated[str, Field(strict=True)] = Field(alias="resourceId")
    resource_type: Annotated[str, Field(strict=True)] = Field(alias="resourceType")
    scope_resource_id: Optional[Annotated[str, Field(strict=True)]] = Field(default=None, alias="scopeResourceId")
    scope_resource_type: Optional[Annotated[str, Field(strict=True)]] = Field(default=None, alias="scopeResourceType")
    subject_user_id: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="subjectUserId")
    tenant_code: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="tenantCode")
    __properties: ClassVar[List[str]] = ["permission", "resourceId", "resourceType", "scopeResourceId", "scopeResourceType", "subjectUserId", "tenantCode"]

    @field_validator('permission')
    def permission_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Z][A-Z0-9_]*", value):
            raise ValueError(r"must validate the regular expression /[A-Z][A-Z0-9_]*/")
        return value

    @field_validator('resource_id')
    def resource_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{1,21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{1,21}/")
        return value

    @field_validator('resource_type')
    def resource_type_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"IAM_USER|IAM_TEAM|IAM_POSITION|IAM_ROLE|KB_CATEGORY|SYS_CONFIG|OAUTH2_CLIENT", value):
            raise ValueError(r"must validate the regular expression /IAM_USER|IAM_TEAM|IAM_POSITION|IAM_ROLE|KB_CATEGORY|SYS_CONFIG|OAUTH2_CLIENT/")
        return value

    @field_validator('scope_resource_id')
    def scope_resource_id_validate_regular_expression(cls, value):

        if value is None:
            return value

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{21}/")
        return value

    @field_validator('scope_resource_type')
    def scope_resource_type_validate_regular_expression(cls, value):

        if value is None:
            return value

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"IAM_TEAM", value):
            raise ValueError(r"must validate the regular expression /IAM_TEAM/")
        return value

    @field_validator('subject_user_id')
    def subject_user_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{21}/")
        return value

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "permission": obj.get("permission"),
            "resourceId": obj.get("resourceId"),
            "resourceType": obj.get("resourceType"),
            "scopeResourceId": obj.get("scopeResourceId"),
            "scopeResourceType": obj.get("scopeResourceType"),
            "subjectUserId": obj.get("subjectUserId"),
            "tenantCode": obj.get("tenantCode")
        })
        return _obj
