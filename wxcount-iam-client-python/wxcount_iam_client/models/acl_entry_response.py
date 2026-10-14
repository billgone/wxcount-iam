  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictBool, StrictStr, field_validator
from typing import Any, ClassVar, Dict, List, Optional
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class AclEntryResponse(BaseModel):
     # noqa: E501
    is_denied: Optional[StrictBool] = Field(default=None, alias="isDenied")
    resource_id: Optional[StrictStr] = Field(default=None, alias="resourceId")
    resource_type: Optional[StrictStr] = Field(default=None, alias="resourceType")
    role_code: Optional[StrictStr] = Field(default=None, alias="roleCode")
    role_id: Optional[StrictStr] = Field(default=None, alias="roleId")
    role_name: Optional[StrictStr] = Field(default=None, alias="roleName")
    scope_resource_id: Optional[StrictStr] = Field(default=None, alias="scopeResourceId")
    scope_resource_type: Optional[StrictStr] = Field(default=None, alias="scopeResourceType")
    source: Optional[StrictStr] = None
    source_team_id: Optional[StrictStr] = Field(default=None, alias="sourceTeamId")
    subject_id: Optional[StrictStr] = Field(default=None, alias="subjectId")
    subject_type: Optional[StrictStr] = Field(default=None, alias="subjectType")
    __properties: ClassVar[List[str]] = ["isDenied", "resourceId", "resourceType", "roleCode", "roleId", "roleName", "scopeResourceId", "scopeResourceType", "source", "sourceTeamId", "subjectId", "subjectType"]

    @field_validator('source')
    def source_validate_enum(cls, value):

        if value is None:
            return value

        if value not in set(['DIRECT', 'INHERITED', 'SCOPE']):
            raise ValueError("must be one of enum values ('DIRECT', 'INHERITED', 'SCOPE')")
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
            "isDenied": obj.get("isDenied"),
            "resourceId": obj.get("resourceId"),
            "resourceType": obj.get("resourceType"),
            "roleCode": obj.get("roleCode"),
            "roleId": obj.get("roleId"),
            "roleName": obj.get("roleName"),
            "scopeResourceId": obj.get("scopeResourceId"),
            "scopeResourceType": obj.get("scopeResourceType"),
            "source": obj.get("source"),
            "sourceTeamId": obj.get("sourceTeamId"),
            "subjectId": obj.get("subjectId"),
            "subjectType": obj.get("subjectType")
        })
        return _obj
