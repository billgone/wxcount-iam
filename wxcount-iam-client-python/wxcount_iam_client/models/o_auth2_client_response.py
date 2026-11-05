  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictInt, StrictStr
from typing import Any, ClassVar, Dict, List, Optional
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class OAuth2ClientResponse(BaseModel):
     # noqa: E501
    access_token_ttl_seconds: Optional[StrictInt] = Field(default=None, alias="accessTokenTtlSeconds")
    client_id: Optional[StrictStr] = Field(default=None, alias="clientId")
    client_name: Optional[StrictStr] = Field(default=None, alias="clientName")
    grant_types: Optional[List[StrictStr]] = Field(default=None, alias="grantTypes")
    scopes: Optional[List[StrictStr]] = None
    status: Optional[StrictStr] = None
    tenant_code: Optional[StrictStr] = Field(default=None, alias="tenantCode")
    __properties: ClassVar[List[str]] = ["accessTokenTtlSeconds", "clientId", "clientName", "grantTypes", "scopes", "status", "tenantCode"]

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
            "accessTokenTtlSeconds": obj.get("accessTokenTtlSeconds"),
            "clientId": obj.get("clientId"),
            "clientName": obj.get("clientName"),
            "grantTypes": obj.get("grantTypes"),
            "scopes": obj.get("scopes"),
            "status": obj.get("status"),
            "tenantCode": obj.get("tenantCode")
        })
        return _obj
